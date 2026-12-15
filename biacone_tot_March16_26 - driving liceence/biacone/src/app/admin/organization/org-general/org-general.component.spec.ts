import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { OrgGeneralComponent } from './org-general.component';

describe('OrgGeneralComponent', () => {
  let component: OrgGeneralComponent;
  let fixture: ComponentFixture<OrgGeneralComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ OrgGeneralComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrgGeneralComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
