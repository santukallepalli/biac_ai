import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { SecurityclearenceComponent } from './securityclearence.component';

describe('SecurityclearenceComponent', () => {
  let component: SecurityclearenceComponent;
  let fixture: ComponentFixture<SecurityclearenceComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ SecurityclearenceComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SecurityclearenceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
