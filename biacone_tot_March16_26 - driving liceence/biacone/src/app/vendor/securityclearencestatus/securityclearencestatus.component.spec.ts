import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { SecurityclearencestatusComponent } from './securityclearencestatus.component';

describe('SecurityclearencestatusComponent', () => {
  let component: SecurityclearencestatusComponent;
  let fixture: ComponentFixture<SecurityclearencestatusComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SecurityclearencestatusComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SecurityclearencestatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
