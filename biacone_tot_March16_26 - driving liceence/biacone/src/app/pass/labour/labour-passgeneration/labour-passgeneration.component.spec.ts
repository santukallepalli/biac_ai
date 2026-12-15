import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { LabourPassgenerationComponent } from './labour-passgeneration.component';

describe('LabourPassgenerationComponent', () => {
  let component: LabourPassgenerationComponent;
  let fixture: ComponentFixture<LabourPassgenerationComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ LabourPassgenerationComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LabourPassgenerationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
